/*
 * Copyright (C) 2026 FeatJAR-Development-Team
 *
 * This file is part of FeatJAR-formula.
 *
 * formula is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3.0 of the License,
 * or (at your option) any later version.
 *
 * formula is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with formula. If not, see <https://www.gnu.org/licenses/>.
 *
 * See <https://github.com/FeatureIDE/FeatJAR-formula> for further information.
 */
package de.featjar.analysis;

import java.util.Optional;
import java.util.stream.Collectors;

import de.featjar.base.cli.Option;
import de.featjar.base.cli.OptionParser;
import de.featjar.base.cli.Options;
import de.featjar.base.computation.IComputation;
import de.featjar.formula.computation.ComputeCNFFormula;
import de.featjar.formula.computation.ComputeNNFFormula;
import de.featjar.formula.structure.IFormula;
import de.featjar.base.data.Result;


/**
 * Checks whether the formula has a solution.
 * (supported by Cadical, Kissat, JavaSMT, SAT4J, Ganak and SharpSAT by implementing {@link IHasSolution})
 */
public class HasSolutionCommand extends ASolverCommand<Boolean> {
    /**
     * Option for specifying the solver.
     */
    public static final Option<IHasSolution> SOLVER_TYPE = Options.newChoiceOption(
            "solver-type", name -> Result.ofOptional(
            HasSolution.getInstance().getSolverByName(name)),
            HasSolution.getInstance().getExtensions().stream()
                                .map(IAnalysis::getName)
                               .collect(Collectors.toList()))
        .setDescription("Type of the solver");

   
    public IComputation<Boolean> newAnalysis(
            OptionParser optionParser, IComputation<IFormula> formula) {
        return optionParser.get(SOLVER_TYPE).hasSolution(formula.map(ComputeNNFFormula::new)
                .map(ComputeCNFFormula::new));
    }

    @Override
    public Optional<String> getShortName() {
        return Optional.of("has-solution");
    }
}
